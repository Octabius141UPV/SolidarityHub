package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.backend.Pagina;
import com.is1102.solidarityhub.layerbackend.dtos.*;
import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;
import com.is1102.solidarityhub.layerbackend.models.ObjetoNecesidad;
import com.is1102.solidarityhub.layerbackend.models.Urgencia;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datepicker.DatePickerVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.*;
import com.vaadin.flow.component.grid.dataview.GridListDataView;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.FontIcon;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.select.SelectVariant;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.task.TaskExecutor;
import org.vaadin.addons.componentfactory.spinner.Spinner;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@PageTitle("Necesidades")
@Route(value="necesidades",layout=MainLayout.class)
public class NecesidadesView extends VerticalLayout {

    private final TaskExecutor taskExecutor;

    private List<LocalizacionDTO> localizaciones;
    private List<HabilidadDTO> habilidades;
    private List<CategoriaDTO> categorias;
    private List<AfectadoDTO> afectados;
    private List<TareaDTO> tareas;

    private final Grid<NecesidadDTO> grid = new Grid<>(NecesidadDTO.class, false);
    private final List<NecesidadDTO> necesidades = new ArrayList<>();
    GridListDataView<NecesidadDTO> dataGrid;
    NeedFilter needFilter;

    public NecesidadesView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        setMargin(false);

        initNecesidadesView();
    }

    private void initNecesidadesView(){
        anadirTituloView();
        anadirGrid();

        dataGrid = grid.setItems(necesidades);
        needFilter = new NeedFilter(dataGrid);

        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> ui.access(this::generarColumnasGrid));
            taskExecutor.execute(() -> {
                ui.access(()->grid.setEmptyStateComponent(cargandoDatos()));
                localizaciones = BackendService.getFromBackend(BackendService.BACKEND + "/api/localizaciones", new ParameterizedTypeReference<List<LocalizacionDTO>>() {}).getData();
                habilidades = BackendService.getFromBackend(BackendService.BACKEND+"/api/habilidades", new ParameterizedTypeReference<List<HabilidadDTO>>() {}).getData();
                categorias = BackendService.getFromBackend(BackendService.BACKEND+"/api/categorias/ligeras", new ParameterizedTypeReference<List<CategoriaDTO>>() {}).getData();
                tareas = BackendService.getFromBackend(BackendService.BACKEND+"/api/tareas/normales", new ParameterizedTypeReference<List<TareaDTO>>() {}).getData();
                afectados = new ObjetoAfectado().obtenerAfectados();
                necesidades.clear();
                BackendObject<Pagina<NecesidadDTO>> paginaNecesidades = BackendService.getFromBackend(BackendService.BACKEND+"/api/necesidades/pagina/0/20", new ParameterizedTypeReference<>(){});
                necesidades.addAll(paginaNecesidades.getData().getContent());
                ui.access(()->dataGrid.refreshAll());
                for(int i = 1; i < paginaNecesidades.getData().getTotalPages()+1; i++){
                    BackendObject<Pagina<NecesidadDTO>> necesidadP = BackendService.getFromBackend(BackendService.BACKEND+"/api/necesidades/pagina/"+i+"/20", new ParameterizedTypeReference<>(){});
                    necesidades.addAll(necesidadP.getData().getContent());
                    ui.access(()->{
                        dataGrid.refreshAll();
                    });
                }
                ui.access(() -> {
                    Notification notification = Notification.show("Datos cargados correctamente");
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.setPosition(Notification.Position.BOTTOM_END);
                    notification.setDuration(2000);
                    grid.setEmptyStateComponent(new Div("No se han encontrado necesidades."));
                });
            });
        });
    }

    private void anadirTituloView(){
        DrawerToggle toggle = new DrawerToggle();

        H2 viewTitle = new H2("Necesidades");
        viewTitle.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout wrapper = new HorizontalLayout(toggle, viewTitle);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);
        wrapper.setSpacing(false);
        wrapper.setPadding(false);
        wrapper.setMargin(false);

        add(wrapper);

        Hr hr = new Hr();
        hr.getStyle().set("margin", "0");

        add(hr);
    }

    private void anadirGrid(){
        generarGrid();
        VerticalLayout gridLayout = new VerticalLayout();
        gridLayout.setSizeFull();
        gridLayout.addClassName(LumoUtility.Padding.MEDIUM);
        gridLayout.add(grid);
        gridLayout.setSpacing(false);

        add(gridLayout);
    }

    private void generarGrid(){

        grid.setSizeFull();
        grid.getStyle().set("border-radius", "12px")
                .set("overflow", "hidden");
        grid.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);

        //generarColumnasGrid();
    }

    private void generarColumnasGrid(){
        Grid.Column<NecesidadDTO> archivadaCol = grid.addComponentColumn(necesidad -> createStatusIcon(!necesidad.isArchivada()))
                .setTooltipGenerator(necesidad -> {
                    if(necesidad.isArchivada()) return "Archivada";
                    else return "Activa";
                })
                .setWidth("100px").setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(necesidad -> {
                    if (necesidad.isArchivada()) return 0;
                    else return 1;
                });
        Grid.Column<NecesidadDTO> nombreCol = grid.addColumn(NecesidadDTO::getNombre).setWidth("125px");
        Grid.Column<NecesidadDTO> descripcionCol = grid.addColumn(NecesidadDTO::getDescripcion).setWidth("160px");
        Grid.Column<NecesidadDTO> urgenciaCol = grid.addColumn(NecesidadDTO::getUrgencia).setWidth("120px").setTextAlign(ColumnTextAlign.CENTER);
        Grid.Column<NecesidadDTO> fechaCol = grid.addColumn(necesidad ->
                String.format("%04d-%02d-%02d (%02d:%02d:%02d)",
                        necesidad.getFechaCreacion().getYear(),
                        necesidad.getFechaCreacion().getMonthValue(),
                        necesidad.getFechaCreacion().getDayOfMonth(),
                        necesidad.getFechaCreacion().getHour(),
                        necesidad.getFechaCreacion().getMinute(),
                        necesidad.getFechaCreacion().getSecond())
        ).setWidth("210px");

        Grid.Column<NecesidadDTO> categoriaCol = grid.addColumn(necesidad->{
            for (CategoriaDTO categoria : categorias) {
                if (categoria.getIdCategoria().equals(necesidad.getIdCategoria())) {
                    return categoria.getNombre();
                }
            }
            return "Ninguna";
        }).setWidth("180px").setTextAlign(ColumnTextAlign.CENTER);

        Grid.Column<NecesidadDTO> habilidadesCol = generarColumnaHabilidades().setWidth("190px");

        Grid.Column<NecesidadDTO> tareaCol = grid.addColumn(necesidadDTO -> {
            for (TareaDTO tarea : tareas) {
                if (tarea.getIdTarea().equals(necesidadDTO.getIdTarea())) {
                    return tarea.getTitulo();
                }
            }
            return "Ninguna";
        }).setWidth("180px");
        Grid.Column<NecesidadDTO> afectadoCol = grid.addColumn(necesidadDTO -> {
            for (AfectadoDTO afectado : afectados) {
                if (afectado.getIdAfectado().equals(necesidadDTO.getIdAfectado())) {
                    return afectado.getNombre() + " " + afectado.getApellidos();
                }
            }
            return "Ninguno";
        }).setWidth("180px");

       Grid.Column<NecesidadDTO> localizacionCol = grid.addColumn(necesidad -> {
            for (LocalizacionDTO localizacion : localizaciones) {
                if (localizacion.getIdLocalizacion().equals(necesidad.getIdLocalizacion())) {
                    return localizacion.getLatitud()+", "+localizacion.getLongitud();
                }
            }
            return "No disponible";
        }).setWidth("180px");

        grid.getColumns().forEach(column -> {
            column.setResizable(true);
            column.setFlexGrow(1);
            //if(!column.equals(necesidadesCol))
            column.setSortable(true);
        });

        grid.getHeaderRows().clear();
        HeaderRow headerRow = grid.appendHeaderRow();

        headerRow.getCell(nombreCol).setComponent(
                generarFiltro("Nombre", needFilter::setNombre));

        headerRow.getCell(descripcionCol).setComponent(
                generarFiltro("Descripción", needFilter::setDescripcion));

        headerRow.getCell(urgenciaCol).setComponent(
                generarFiltro("Urgencia", needFilter::setUrgencia));

        headerRow.getCell(categoriaCol).setComponent(
                generarFiltro("Categoría", needFilter::setCategoria));

        headerRow.getCell(habilidadesCol).setComponent(generarHeaderTexto("Habilidades"));

        headerRow.getCell(fechaCol).setComponent(
                generarFiltroFecha(needFilter::setFecha));

        headerRow.getCell(localizacionCol).setComponent(generarHeaderTexto("Localización"));

        headerRow.getCell(afectadoCol).setComponent(
                generarFiltro("Afectado", needFilter::setAfectado));

        headerRow.getCell(tareaCol).setComponent(
                generarFiltro("Tarea", needFilter::setTarea));

        headerRow.getCell(archivadaCol).setComponent(
                generarFiltroActivo(needFilter::setArchivada));

        grid.sort(GridSortOrder.desc(archivadaCol).build());
    }

    private static Component generarFiltro(String labelText,
                                           Consumer<String> filterChangeConsumer) {

        NativeLabel label = new NativeLabel(labelText);
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");
        TextField textField = new TextField();
        textField.setValueChangeMode(ValueChangeMode.EAGER);
        textField.setClearButtonVisible(true);
        textField.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        textField.setWidthFull();
        textField.getStyle().set("max-width", "100%");
        textField.addValueChangeListener(
                e -> filterChangeConsumer.accept(e.getValue()));
        VerticalLayout layout = new VerticalLayout(label, textField);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static Component generarFiltroFecha(Consumer<LocalDate> filterChangeConsumer) {

        NativeLabel label = new NativeLabel("Fecha registro");
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");

        DatePicker datePicker = new DatePicker();
        DatePicker.DatePickerI18n spI18n = getDatePickerI18n();

        datePicker.setI18n(spI18n);
        //datePicker.setPlaceholder("DD-MM-AAAA");
        datePicker.setClearButtonVisible(true);
        datePicker.addThemeVariants(DatePickerVariant.LUMO_SMALL);
        datePicker.setWidthFull();
        datePicker.getStyle().set("max-width", "100%");
        datePicker.addValueChangeListener(
                e -> filterChangeConsumer.accept(e.getValue()));
        VerticalLayout layout = new VerticalLayout(label, datePicker);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static DatePicker.DatePickerI18n getDatePickerI18n() {
        DatePicker.DatePickerI18n spI18n = new DatePicker.DatePickerI18n();
        spI18n.setMonthNames(List.of("Enero", "Febrero", "Marzo", "Abril",
                "Mayo", "Junio", "Juli", "Agosto", "Septiembre", "Octubre",
                "Noviembre", "Diciembre"));
        spI18n.setWeekdays(List.of("Domingo", "Lunes", "Martes",
                "Miércoles", "Jueves", "Viernes", "Sábado"));
        spI18n.setWeekdaysShort(
                List.of("Do", "Lu", "Ma", "Mi", "Ju", "Vi", "Sá"));
        spI18n.setToday("Hoy");
        spI18n.setCancel("Cancelar");
        spI18n.setFirstDayOfWeek(1);
        spI18n.setDateFormat("yyyy-MM-dd");
        return spI18n;
    }

    private static Component generarFiltroActivo(Consumer<String> filterChangeConsumer) {

        NativeLabel label = new NativeLabel("Estado");
        label.getStyle().set("padding-top", "0px")
                .set("font-size", "var(--lumo-font-size-xs)");
        Select<String> select = new Select<>();
        select.setItems("Cualquiera","Archivada", "Activa");
        select.addThemeVariants(SelectVariant.LUMO_SMALL);
        select.setWidthFull();
        select.getStyle().set("max-width", "100%");
        select.addValueChangeListener(e -> filterChangeConsumer.accept(e.getValue()));

        VerticalLayout layout = new VerticalLayout(label, select);
        layout.getThemeList().clear();
        layout.getThemeList().add("spacing-xs");

        return layout;
    }

    private static class NeedFilter {
        private final GridListDataView<NecesidadDTO> dataView;
        private String nombre;
        private String descripcion;
        private Date fecha;
        private Urgencia urgencia;
        private String categoria;
        private String tarea;
        private String afectado;
        private Boolean archivada;

        public NeedFilter(GridListDataView<NecesidadDTO> dataView) {
            this.dataView = dataView;
            this.dataView.addFilter(this::test);
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
            this.dataView.refreshAll();
        }

        public void setDescripcion(String descripcion) {
            this.descripcion = descripcion;
            this.dataView.refreshAll();
        }

        public void setFecha(LocalDate fecha) {
            if (fecha == null)
                this.fecha = null;
            else
                this.fecha = Date.valueOf(fecha);
            this.dataView.refreshAll();
        }

        public void setUrgencia(String urgencia) {
            this.urgencia = Urgencia.valueOf(urgencia);
            this.dataView.refreshAll();
        }

        public void setCategoria(String categoria) {
            this.categoria = categoria;
            this.dataView.refreshAll();
        }

        public void setAfectado(String afectado) {
            this.afectado = afectado;
            this.dataView.refreshAll();
        }

        public void setTarea(String tarea) {
            this.tarea = tarea;
            this.dataView.refreshAll();
        }

        public void setArchivada(String archivada) {
            if(archivada.equals("Cualquiera"))
                this.archivada = null;
            else
                this.archivada = archivada.equals("Archivada");
            this.dataView.refreshAll();
        }

        public boolean test(NecesidadDTO necesidad) {
            boolean matchesArchivada = archivada == null ||necesidad.isArchivada()==archivada;
            boolean matchesNombre = matches(necesidad.getNombre(), nombre);
            boolean matchesDescripcion = matches(necesidad.getDescripcion(), descripcion);
            boolean matchesFecha = fecha == null || necesidad.getFechaCreacion().toLocalDate().isEqual(fecha.toLocalDate());
            boolean matchesUrgencia = urgencia == null;
            //boolean matchesCategoria = categoria == null || necesidad.getIdCategoria().toString().equals(categoria);
            //boolean matchesAfectado = afectado == null || necesidad.getIdAfectado().toString().equals(afectado);
            //boolean matchesTarea = tarea == null || necesidad.getIdTarea().toString().equals(tarea);


            return matchesArchivada && matchesNombre && matchesDescripcion && matchesFecha;
            //                    && matchesUrgencia && matchesCategoria && matchesAfectado && matchesTarea;
        }

        private boolean matches(String value, String searchTerm) {
            return searchTerm == null || searchTerm.isEmpty()
                    || value.toLowerCase().contains(searchTerm.toLowerCase());
        }
    }

    private Icon createStatusIcon(Boolean estado) {
        Icon icon;
        if(estado==null) {
            icon = VaadinIcon.QUESTION.create();
            icon.getElement().getThemeList().add("badge contrast");
        }else if (estado) {
            icon = VaadinIcon.CHECK.create();
            icon.getElement().getThemeList().add("badge success");
        } else {
            icon = VaadinIcon.CLOSE_SMALL.create();
            icon.getElement().getThemeList().add("badge error");
        }
        icon.getStyle().set("padding", "var(--lumo-space-xs");
        return icon;
    }

    private Grid.Column<NecesidadDTO> generarColumnaHabilidades(){
        return grid.addComponentColumn(necesidad -> {
            int contador;
            if(necesidad.getIdsHabilidades()==null) contador = 0;
            else contador = necesidad.getIdsHabilidades().size();

            Icon icon;
            String color;

            VerticalLayout desplegable = new VerticalLayout();
            desplegable.setSizeFull();

            if (contador != 0){
                icon = VaadinIcon.CHECK_CIRCLE.create();
                color = "hsl(214, 90%, 48%)";
            }else{
                icon = VaadinIcon.QUESTION_CIRCLE.create();
                color = "hsla(214, 82.5%, 90%, 0.595)";
            }

            icon.getStyle().set("width", "var(--lumo-icon-size-s)").set("height", "var(--lumo-icon-size-s)");

            HorizontalLayout columnaListTexto = new HorizontalLayout();
            if(contador==1)
                columnaListTexto.add(icon, new Span(contador+" habilidad"));
            else
                columnaListTexto.add(icon, new Span(contador+" habilidades"));
            columnaListTexto.setSpacing("10px");
            columnaListTexto.getStyle().set("color", color);
            columnaListTexto.setAlignItems(Alignment.CENTER);

            if(contador!=0){
                FontIcon expand = new FontIcon("fa","fa-up-right-and-down-left-from-center");
                expand.getStyle().set("color", "var(--lumo-primary-color-50pct)");
                columnaListTexto.getStyle().set("cursor", "pointer");
                expand.setSize("0.8rem");
                columnaListTexto.addClickListener(event -> {
                    Dialog dialog = new Dialog();
                    dialog.setCloseOnEsc(true);
                    dialog.setCloseOnOutsideClick(true);
                    dialog.setWidth("75%");
                    dialog.setHeight("75%");
                    dialog.setHeaderTitle("Habilidades de la necesidad " + necesidad.getNombre()+":");

                    dialog.add(generarGridHabilidades(necesidad));
                    Button cerrarButton = new Button("Cerrar", e -> dialog.close());
                    cerrarButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                    dialog.getFooter().add(cerrarButton);

                    dialog.open();
                });
                columnaListTexto.add(expand);
            }

            return columnaListTexto;
        });
    }

    private Grid<HabilidadDTO> generarGridHabilidades(NecesidadDTO necesidad) {
        Grid<HabilidadDTO> gridHabilidades = new Grid<>(HabilidadDTO.class, false);
        gridHabilidades.addThemeVariants(GridVariant.LUMO_COLUMN_BORDERS);
        gridHabilidades.setSizeFull();
        gridHabilidades.addColumn(HabilidadDTO::getNombre).setHeader("Nombre").setFlexGrow(1).setWidth("30%");
        gridHabilidades.addColumn(HabilidadDTO::getDescripcion).setHeader("Descripción").setFlexGrow(1).setWidth("55%");
        gridHabilidades.addColumn(habilidadDTO -> habilidadDTO.getTipo().substring(0, 1).toUpperCase() + habilidadDTO.getTipo().substring(1).toLowerCase()).setHeader("Tipo").setFlexGrow(1).setWidth("12%");
        gridHabilidades.getStyle().set("border-radius", "12px");
        gridHabilidades.getStyle().set("overflow", "hidden");

        gridHabilidades.getColumns().forEach(column -> column.setResizable(true));

        List<HabilidadDTO> habilidadesNecesidad = new ArrayList<>();
        for (Long idHabilidad : necesidad.getIdsHabilidades()) {
            for(HabilidadDTO habilidad : habilidades){
                if(habilidad.getIdHabilidad().equals(idHabilidad)){
                    habilidadesNecesidad.add(habilidad);
                }
            }
        }
        gridHabilidades.setItems(habilidadesNecesidad);
        return gridHabilidades;
    }

    private VerticalLayout generarHeaderTexto(String texto){
        VerticalLayout layout = new VerticalLayout();
        layout.add(new Text(texto));
        layout.getStyle().set("padding-left","0px");
        return layout;
    }

    private Component cargandoDatos() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setJustifyContentMode(JustifyContentMode.CENTER);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMargin(false);
        layout.setSpacing(true);
        layout.setPadding(false);
        layout.setSizeFull();

        Span cargando = new Span("Cargando datos...");
        cargando.getStyle().set("font-size", "20px");

        Spinner spinner = new Spinner();
        spinner.setSize("20px");
        spinner.setLoading(true);

        layout.add(cargando, spinner);

        return layout;
    }
}


